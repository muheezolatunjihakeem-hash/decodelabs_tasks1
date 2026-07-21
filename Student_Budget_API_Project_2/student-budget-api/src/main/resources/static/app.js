const API="/api/transactions";
const rows=document.querySelector("#rows");
const form=document.querySelector("#form");
const message=document.querySelector("#message");
const date=document.querySelector("#date");
date.value=new Date().toISOString().split("T")[0];

const money=v=>new Intl.NumberFormat("en-IE",{style:"currency",currency:"EUR"}).format(v);

async function request(url,options={}){
  const response=await fetch(url,options);
  if(response.status===204)return null;
  const data=await response.json();
  if(!response.ok){
    const validation=data.validationErrors?Object.values(data.validationErrors).join(", "):"";
    throw new Error(validation||data.message||"Request failed");
  }
  return data;
}

async function load(){
  try{
    const [items,s]=await Promise.all([request(API),request(API+"/summary")]);
    rows.innerHTML=items.map(t=>`<tr><td>${t.date}</td><td>${safe(t.title)}</td>
      <td>${safe(t.category)}</td><td>${t.type}</td><td>${money(t.amount)}</td>
      <td><button class="delete" data-id="${t.id}">Delete</button></td></tr>`).join("");
    document.querySelector("#income").textContent=money(s.totalIncome);
    document.querySelector("#expenses").textContent=money(s.totalExpenses);
    document.querySelector("#balance").textContent=money(s.balance);
  }catch(e){show(e.message,true)}
}

form.addEventListener("submit",async e=>{
  e.preventDefault();
  const body={
    title:document.querySelector("#title").value,
    amount:Number(document.querySelector("#amount").value),
    type:document.querySelector("#type").value,
    category:document.querySelector("#category").value,
    date:date.value,
    description:document.querySelector("#description").value
  };
  try{
    await request(API,{method:"POST",headers:{"Content-Type":"application/json"},body:JSON.stringify(body)});
    form.reset();date.value=new Date().toISOString().split("T")[0];
    show("Transaction added successfully.");await load();
  }catch(e){show(e.message,true)}
});

rows.addEventListener("click",async e=>{
  const b=e.target.closest("button[data-id]");if(!b)return;
  try{await request(API+"/"+b.dataset.id,{method:"DELETE"});show("Transaction deleted.");await load()}
  catch(err){show(err.message,true)}
});

document.querySelector("#refresh").addEventListener("click",load);
function show(text,error=false){message.textContent=text;message.style.color=error?"#b42318":"#16794b"}
function safe(value){const d=document.createElement("div");d.textContent=value??"";return d.innerHTML}
load();
